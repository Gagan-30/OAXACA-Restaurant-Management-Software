import React, {useState, useEffect} from 'react';
import {Modal, Button, Form} from 'react-bootstrap';
import type {MenuItem} from '../../types/MenuItem';

interface Props {
    show: boolean;
    onHide: () => void;
    item: MenuItem;
    onSave: (item: MenuItem) => void;
}

const EditItemModal: React.FC<Props> = ({show, onHide, item, onSave}) => {
    // Local state for editable fields
    const [name, setName] = useState(item.name);
    const [description, setDescription] = useState(item.description);
    const [price, setPrice] = useState(item.price);

    // Update local state when a different item is passed
    useEffect(() => {
        setName(item.name);
        setDescription(item.description);
        setPrice(item.price);
    }, [item]);

    // Handle Save Button Click
    const handleSave = () => {
        if (!name.trim() || price <= 0) return; // simple validation
        onSave({...item, name: name.trim(), description: description.trim(), price});
    };

    return (<Modal show={show} onHide={onHide} centered>
            <Modal.Header closeButton>
                {/* Modal Title */}
                <Modal.Title>Edit Menu Item</Modal.Title>
            </Modal.Header>
            <Modal.Body>
                <Form>
                    {/* Name Input */}
                    <Form.Group className="mb-3">
                        <Form.Label>Name</Form.Label>
                        <Form.Control
                            value={name}
                            onChange={(e) => setName(e.target.value)}
                        />
                    </Form.Group>

                    {/* Description Input */}
                    <Form.Group className="mb-3">
                        <Form.Label>Description</Form.Label>
                        <Form.Control
                            as="textarea"
                            rows={3}
                            value={description}
                            onChange={(e) => setDescription(e.target.value)}
                        />
                    </Form.Group>

                    {/* Price Input */}
                    <Form.Group className="mb-3">
                        <Form.Label>Price (£)</Form.Label>
                        <Form.Control
                            type="number"
                            step="0.01"
                            value={price}
                            onChange={(e) => setPrice(Number(e.target.value))}
                        />
                    </Form.Group>
                </Form>
            </Modal.Body>
            <Modal.Footer>
                {/* Cancel Button */}
                <Button variant="secondary" onClick={onHide}>
                    Cancel
                </Button>

                {/* Save Button */}
                <Button variant="primary" onClick={handleSave}>
                    Save
                </Button>
            </Modal.Footer>
        </Modal>);
};

export default EditItemModal;