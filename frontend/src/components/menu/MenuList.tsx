import React, {useState} from 'react';
import {Card, Badge, Button, Form} from 'react-bootstrap';
import type {MenuItem} from '../../types/MenuItem';
import EditItemModal from './EditItemModal';
import './MenuList.css';

type MenuListProps = {
    items: MenuItem[]; setItems: React.Dispatch<React.SetStateAction<MenuItem[]>>;
};

const MenuList: React.FC<MenuListProps> = ({items, setItems}) => {
    // State for currently editing item
    const [editingItem, setEditingItem] = useState<MenuItem | null>(null);

    // Toggle availability of an item
    const toggleAvailability = (id: string) => {
        setItems((prev) => prev.map((i) => (i.id === id ? {...i, available: !i.available} : i)));
    };

    // Delete an item from the list
    const deleteItem = (id: string) => {
        setItems((prev) => prev.filter((i) => i.id !== id));
    };

    // Save edits made to an item
    const saveEdit = (updated: MenuItem) => {
        setItems((prev) => prev.map((i) => (i.id === updated.id ? updated : i)));
        setEditingItem(null);
    };

    return (<>
            <div className="menu-list">
                {items.map((item) => (<div key={item.id} className="menu-item-card">
                        <Card>
                            <Card.Body>
                                {/* Item Name and Description */}
                                <div className="d-flex justify-content-between mb-2">
                                    <div>
                                        <h5>{item.name}</h5>
                                        <p className="text-muted">{item.description}</p>
                                    </div>

                                    {/* Price and Availability Badge */}
                                    <div className="text-end">
                                        <h5>£{item.price.toFixed(2)}</h5>
                                        <Badge bg={item.available ? 'success' : 'secondary'}>
                                            {item.available ? 'Available' : 'Unavailable'}
                                        </Badge>
                                    </div>
                                </div>

                                {/* Availability Switch and Action Buttons */}
                                <div className="d-flex justify-content-between mt-3">
                                    {/* Toggle Availability Switch */}
                                    <Form.Check
                                        type="switch"
                                        label="Available"
                                        checked={item.available}
                                        onChange={() => toggleAvailability(item.id)}
                                    />

                                    {/* Edit & Delete Buttons */}
                                    <div className="d-flex gap-2">
                                        {/* Edit Item Button */}
                                        <Button
                                            size="sm"
                                            variant="primary"
                                            onClick={() => setEditingItem(item)}
                                        >
                                            Edit
                                        </Button>

                                        {/* Delete Item Button */}
                                        <Button
                                            size="sm"
                                            variant="danger"
                                            onClick={() => deleteItem(item.id)}
                                        >
                                            Delete
                                        </Button>
                                    </div>
                                </div>
                            </Card.Body>
                        </Card>
                    </div>))}
            </div>

            {/* Edit Item Modal */}
            {editingItem && (<EditItemModal
                    show={!!editingItem}
                    onHide={() => setEditingItem(null)}
                    item={editingItem}
                    onSave={saveEdit}
                />)}
        </>);
};

export default MenuList;