import React, {useState} from 'react';
import {Card, Badge, Button, Form} from 'react-bootstrap';
import type {MenuItem} from '../../types/MenuItem';
import ItemModal from './ItemModal';
import './MenuList.css';

type Props = {
    items: MenuItem[]; setItems: React.Dispatch<React.SetStateAction<MenuItem[]>>; readonly?: boolean;
};

const MenuList: React.FC<Props> = ({items, setItems, readonly = false}) => {
    const [editingItem, setEditingItem] = useState<MenuItem | null>(null);

    const toggleAvailability = (id: string) => {
        setItems((prev) => prev.map((i) => (i.id === id ? {...i, available: !i.available} : i)));
    };

    const deleteItem = (id: string) => {
        setItems((prev) => prev.filter((i) => i.id !== id));
    };

    // Edit: merge ID with updated data
    const saveEdit = (data: Omit<MenuItem, 'id'>) => {
        if (!editingItem) return;
        setItems((prev) => prev.map((i) => i.id === editingItem.id ? {...i, ...data} : i));
        setEditingItem(null);
    };

    return (<>
        <div className="menu-list">
            {items.map((item) => (<div key={item.id} className="menu-item-card">
                <Card>
                    <Card.Body>
                        <div className="d-flex justify-content-between mb-2">
                            <div>
                                <h5>{item.name}</h5>
                                <p className="text-muted">{item.description}</p>
                                <Badge bg="info">{item.category}</Badge> {/* Shows the selected category */}

                                {/* Shows the Allergens */}
                                {item.allergens && item.allergens.length > 0 && (
                                    <div className="mt-2 d-flex flex-wrap gap-1">
                                        {item.allergens.map((a) => (<Badge
                                            key={a}
                                            bg="danger"
                                            className="fw-normal">
                                            {a}
                                        </Badge>))}
                                    </div>)}

                            </div>
                            <div className="text-end">
                                <h5>£{item.price.toFixed(2)}</h5>
                                <Badge bg={item.available ? 'success' : 'secondary'}>
                                    {item.available ? 'Available' : 'Unavailable'}
                                </Badge>
                            </div>
                        </div>

                        {!readonly && (<div className="d-flex justify-content-between mt-3">
                                <Form.Check
                                    type="switch"
                                    label="Available"
                                    checked={item.available}
                                    onChange={() => toggleAvailability(item.id)}
                                />

                                <div className="d-flex gap-2">
                                    <Button
                                        size="sm"
                                        variant="primary"
                                        onClick={() => setEditingItem(item)}
                                    >
                                        Edit
                                    </Button>
                                    <Button
                                        size="sm"
                                        variant="danger"
                                        onClick={() => deleteItem(item.id)}
                                    >
                                        Delete
                                    </Button>
                                </div>
                            </div>)}
                    </Card.Body>
                </Card>
            </div>))}
        </div>

        {/* Edit Item Modal */}
        {!readonly && editingItem && (<ItemModal
            show={true}
            onHide={() => setEditingItem(null)}
            item={editingItem}
            onSave={saveEdit}
        />)}
    </>);
};

export default MenuList;